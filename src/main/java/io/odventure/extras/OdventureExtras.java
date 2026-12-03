package io.odventure.extras;

import com.mojang.logging.LogUtils;
import io.odventure.extras.command.DimensionCommand;
import io.odventure.extras.command.BonusPackageCommand;
import io.odventure.extras.config.OdventureConfig;
import io.odventure.extras.data.BuiltInDimensions;
import io.odventure.extras.data.DimensionDatapackWriter;
import io.odventure.extras.data.DimensionRegistry;
import io.odventure.extras.data.BonusDataManager;
import io.odventure.extras.data.TeleporterConfig;
import io.odventure.extras.data.TeleporterPositions;
import io.odventure.extras.data.TeleporterResourceWriter;
import io.odventure.extras.guide.OdventureGuide;
import io.odventure.extras.item.GuideBookItem;
import io.odventure.extras.kubejs.TeleporterItemRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod(OdventureExtras.MODID)
public class OdventureExtras
{
    public static final String MODID = "odventure_extras";
    private static final Logger LOGGER = LogUtils.getLogger();

    public OdventureExtras()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OdventureConfig.SPEC);

        // Registered unconditionally: worlds that already contain script-defined
        // dimensions must still load when KubeJS (or this mod's features) are disabled,
        // and the built-in dimensions, their layout, their teleporters and the explosion
        // rule all belong to the mod itself.
        modEventBus.addListener(OdventureExtras::onAddPackFinders);
        modEventBus.addListener(OdventureExtras::onRegisterItems);
        modEventBus.addListener(OdventureExtras::onBuildCreativeTab);
        MinecraftForge.EVENT_BUS.register(this);

        // The guide and its book also work without KubeJS; they need GuideME, which is optional.
        if (isGuidemeLoaded()) {
            OdventureGuide.register();
        }

        if (!isKubeJSLoaded())
        {
            LOGGER.warn("KubeJS not detected - Odventure Extras script features are disabled " +
                    "(no /odventure or /bonuspackage commands). The built-in dimensions, their data pack " +
                    "and their teleporters stay available.");
            return;
        }

        LOGGER.info("Odventure Extras initialized successfully.");
    }

    private static final ResourceLocation GUIDE_BOOK_ID =
            new ResourceLocation(OdventureExtras.MODID, "guide_book");

    private static void onRegisterItems(RegisterEvent event) {
        if (event.getRegistryKey() != ForgeRegistries.Keys.ITEMS) {
            return;
        }
        TeleporterItemRegistry.registerItems(event);
        if (isGuidemeLoaded()) {
            event.register(ForgeRegistries.Keys.ITEMS, GUIDE_BOOK_ID, () -> new GuideBookItem());
        }
    }

    /** Makes the built-in teleporters reachable in creative mode. */
    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) {
            return;
        }
        if (OdventureConfig.builtInTeleporters()) {
            for (TeleporterConfig config : TeleporterItemRegistry.builtInTeleporters()) {
                Item item = ForgeRegistries.ITEMS.getValue(config.getItemId());
                if (item != null && item != Items.AIR) {
                    event.accept(item);
                }
            }
        }
        if (isGuidemeLoaded()) {
            Item guide = ForgeRegistries.ITEMS.getValue(GUIDE_BOOK_ID);
            if (guide != null && guide != Items.AIR) {
                event.accept(guide);
            }
        }
    }

    /**
     * Publishes the generated teleporter models as a client resource pack. Client resources
     * never enter the server data pack repository, so this cannot affect world settings.
     * Dimension data instead lives inside the world's own {@code datapacks} folder
     * (see {@link DimensionDatapackWriter}) because a mod-registered data pack makes the
     * world-creation screen show the "experimental settings" warning.
     */
    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path folder = TeleporterResourceWriter.packRoot();
        try {
            Files.createDirectories(folder);
            TeleporterResourceWriter.ensurePackMeta();
        } catch (Exception e) {
            LOGGER.warn("Odventure Extras: generated resource pack folder is unavailable: {}", e.toString());
            return;
        }
        addRequiredPack(event, folder, TeleporterResourceWriter.PACK_ID,
                "Odventure Extras generated item models");
    }

    private static void addRequiredPack(AddPackFindersEvent event, Path folder, String packId, String title) {
        event.addRepositorySource(consumer -> {
            Pack.ResourcesSupplier supplier = id -> new PathPackResources(id, folder, true);
            Pack.Info info;
            try {
                info = Pack.readPackInfo(packId, supplier);
            } catch (Exception e) {
                info = new Pack.Info(Component.literal(title), 15, FeatureFlagSet.of());
            }
            consumer.accept(Pack.create(
                    packId,
                    Component.literal(title),
                    true,
                    supplier,
                    info,
                    event.getPackType(),
                    Pack.Position.TOP,
                    true,
                    PackSource.BUILT_IN));
        });
    }

    /**
     * Remembers where a player was before they leave a dimension, so that teleporters using
     * {@code LAST_POSITION} can bring them back to that exact spot.
     */
    @SubscribeEvent
    public void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        TeleporterPositions.remember(player, player.level().dimension());
    }

    /** Same, for logging out while inside a dimension. */
    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TeleporterPositions.remember(player, player.level().dimension());
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        if (!isKubeJSLoaded()) return;

        DimensionCommand.register(event.getDispatcher());
        BonusPackageCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        if (!isKubeJSLoaded()) return;

        // Persist script dimensions into the world's own datapacks folder first, so the next
        // launch can resolve them while opening the world; then inject them for this session.
        try {
            DimensionDatapackWriter.sync(event.getServer(), DimensionRegistry.getCustomDimensions());
        } catch (Exception e) {
            LOGGER.error("Odventure Extras: could not refresh the world dimension data pack: {}", e.toString());
        }

        // Register dimension types and level stems.
        // This fires BEFORE registries are frozen and worlds are created.
        try {
            DimensionRegistry.registerLevelStems(event.getServer());
        } catch (Exception e) {
            LOGGER.error("Odventure Extras: dimension registration failed; script dimensions are unavailable this session: {}",
                    e.toString());
        }
    }

    /** Keeps explosions from destroying blocks in dimensions registered with explosionBreakBlock: false. */
    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (DimensionRegistry.isExplosionProtected(level.dimension())) {
            event.getAffectedBlocks().clear();
        }
    }

    /**
     * Builds the per-chunk pattern of the built-in modular dimension. Only chunks that are
     * generated for the first time are touched, so player edits are never overwritten.
     *
     * <p>Everything happens on the chunk object handed to us; the level is never queried
     * here (see DimensionRegistry#decorateModularChunk for why that matters).
     */
    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (!event.isNewChunk()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        BuiltInDimensions.Definition definition = BuiltInDimensions.byDimension(level.dimension().location());
        if (definition == null || !definition.modular()) {
            return;
        }
        try {
            DimensionRegistry.decorateModularChunk(chunk, definition);
        } catch (Exception e) {
            LOGGER.error("Odventure Extras: could not build the modular platform pattern at {}: {}",
                    chunk.getPos(), e.toString());
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        if (!isKubeJSLoaded()) return;

        // Load bonus data. A hand-edited file must never be able to stop a world
        // from loading, so even an unexpected failure is contained here.
        try {
            BonusDataManager.load(event.getServer());
        } catch (Exception e) {
            LOGGER.error("Odventure Extras: bonus data could not be loaded; starting with empty data: {}", e.toString());
        }

        LOGGER.info("Odventure Extras server started - dimensions and data loaded.");
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        if (!isKubeJSLoaded()) return;

        // Save bonus data
        try {
            BonusDataManager.save();
        } catch (Exception e) {
            LOGGER.error("Odventure Extras: bonus data could not be saved: {}", e.toString());
        }

        LOGGER.info("Odventure Extras server stopping - data saved.");
    }

    public static boolean isKubeJSLoaded()
    {
        try
        {
            Class.forName("dev.latvian.mods.kubejs.KubeJS");
            return true;
        }
        catch (ClassNotFoundException e)
        {
            return false;
        }
    }

    /** GuideME is optional: without it the guide and its book simply do not exist. */
    public static boolean isGuidemeLoaded()
    {
        return ModList.get().isLoaded("guideme");
    }

    public static Logger getLogger()
    {
        return LOGGER;
    }
}
