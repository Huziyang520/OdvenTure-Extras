package io.odventure.extras.data;

import io.odventure.extras.OdventureExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

import java.util.*;

/**
 * 维度注册中心。
 *
 * dimension_type / level_stem 是数据驱动注册表，在数据包加载后即冻结。
 * 唯一可行的运行时注入时机是 ServerAboutToStartEvent（早于 createLevels）：
 * 临时 unfreeze 两个注册表 → 注册 → 重新 freeze。
 */
public class DimensionRegistry {

    public static final String NAMESPACE = "odventure";

    public static final ResourceKey<Level> INDUSTRIAL_SAND_KEY = BuiltInDimensions.sand().dimensionKey();

    public static final ResourceKey<Level> INDUSTRIAL_MODULAR_KEY =
            BuiltInDimensions.all().get(1).dimensionKey();

    /** Same layout as {@link #INDUSTRIAL_MODULAR_KEY}, built from smooth stone and stone bricks. */
    public static final ResourceKey<Level> INDUSTRIAL_MODULAR_STONE_KEY =
            BuiltInDimensions.all().get(2).dimensionKey();

    /** Y of the single platform layer: the block itself, with {@value #VOID_HEIGHT} air blocks below. */
    public static final int PLATFORM_Y = 63;
    public static final int VOID_HEIGHT = PLATFORM_Y;

    private static final Map<ResourceLocation, DimensionConfig> customDimensions = new LinkedHashMap<>();

    public static void registerCustomDimension(DimensionConfig config) {
        customDimensions.put(config.getId(), config);
    }

    public static Collection<DimensionConfig> getCustomDimensions() {
        return Collections.unmodifiableCollection(customDimensions.values());
    }

    public static DimensionConfig getCustomDimension(ResourceLocation id) {
        return customDimensions.get(id);
    }

    public static ResourceKey<Level> getDimensionKey(ResourceLocation id) {
        return ResourceKey.create(Registries.DIMENSION, id);
    }

    public static boolean isDimensionRegistered(ResourceLocation id) {
        return customDimensions.containsKey(id) || isBuiltInDimension(id);
    }

    /** The three dimensions that ship with the mod and cannot be replaced by scripts. */
    public static boolean isBuiltInDimension(ResourceLocation id) {
        return BuiltInDimensions.isBuiltIn(id);
    }

    /** Every built-in dimension id, in the order they are shown to players. */
    public static java.util.List<ResourceLocation> getBuiltInDimensionIds() {
        return BuiltInDimensions.all().stream()
                .map(BuiltInDimensions.Definition::dimensionId)
                .toList();
    }

    /** Whether this dimension gets the per-chunk modular platform pattern. */
    public static boolean isModularDimension(ResourceKey<Level> dimension) {
        BuiltInDimensions.Definition definition = BuiltInDimensions.byDimension(dimension.location());
        return definition != null && definition.modular();
    }

    /**
     * Whether explosions must not destroy blocks in this dimension
     * ({@code explosionBreakBlock: false} in the script, a config option for the built-ins).
     */
    public static boolean isExplosionProtected(ResourceKey<Level> dimension) {
        DimensionConfig config = customDimensions.get(dimension.location());
        if (config != null) {
            return !config.canExplosionBreakBlock();
        }
        if (BuiltInDimensions.isBuiltIn(dimension.location())) {
            return io.odventure.extras.config.OdventureConfig.builtInExplosionProtection();
        }
        return false;
    }

    public static void registerLevelStems(MinecraftServer server) {
        RegistryAccess registryAccess = server.registryAccess();
        Registry<DimensionType> dimTypeRegistry = registryAccess.registryOrThrow(Registries.DIMENSION_TYPE);
        Registry<LevelStem> levelStemRegistry = registryAccess.registryOrThrow(Registries.LEVEL_STEM);
        Registry<Biome> biomeRegistry = registryAccess.registryOrThrow(Registries.BIOME);

        // 数据包注册表在加载后已冻结，必须临时解冻才能注入维度
        unfreeze(dimTypeRegistry);
        unfreeze(levelStemRegistry);
        try {
            registerAll(dimTypeRegistry, levelStemRegistry, biomeRegistry);
        } finally {
            freeze(dimTypeRegistry);
            freeze(levelStemRegistry);
        }
    }

    private static void registerAll(Registry<DimensionType> dimTypeRegistry,
                                    Registry<LevelStem> levelStemRegistry,
                                    Registry<Biome> biomeRegistry) {
        // ---- 内置维度：定义集中在 BuiltInDimensions，注册循环只写一遍 ----
        for (BuiltInDimensions.Definition definition : BuiltInDimensions.all()) {
            ResourceLocation id = definition.dimensionId();
            Holder<DimensionType> holder = getOrCreateType(dimTypeRegistry, id,
                    createDimensionType(false, false, false, false, 15));
            if (!levelStemRegistry.containsKey(id)) {
                Registry.register(levelStemRegistry,
                        ResourceKey.create(Registries.LEVEL_STEM, id),
                        makeLevelStem(holder, biomeRegistry, platformLayers(definition.platform()), false));
            }
        }

        // ---- KubeJS 自定义维度（startup_scripts 收集） ----
        for (DimensionConfig config : customDimensions.values()) {
            ResourceLocation id = config.getId();
            Holder<DimensionType> holder = getOrCreateType(dimTypeRegistry, id,
                    createDimensionType(config.doDaylightCycle(), config.doWeatherCycle(),
                            config.isMobSpawnAllowed(), config.canExplosionBreakBlock(),
                            config.getFixedBrightness()));

            if (!levelStemRegistry.containsKey(id)) {
                List<FlatLayerInfo> layers = new ArrayList<>();
                for (DimensionConfig.LayerConfig layer : config.getLayers()) {
                    net.minecraft.world.level.block.Block block =
                            net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(layer.getBlock());
                    if (block != null) {
                        layers.add(new FlatLayerInfo(layer.getHeight(), block));
                    }
                }
                Registry.register(levelStemRegistry,
                        ResourceKey.create(Registries.LEVEL_STEM, id),
                        makeLevelStem(holder, biomeRegistry, layers, config.isGenerateStructures()));
            }
        }
    }

    /** {@value #VOID_HEIGHT} blocks of air with the platform block on top, at {@value #PLATFORM_Y}. */
    private static List<FlatLayerInfo> platformLayers(net.minecraft.world.level.block.Block platform) {
        List<FlatLayerInfo> layers = new ArrayList<>();
        layers.add(new FlatLayerInfo(VOID_HEIGHT, Blocks.AIR));
        layers.add(new FlatLayerInfo(1, platform));
        return layers;
    }

    /**
     * Turns one chunk of a modular built-in dimension into its planned pattern: the border
     * block around the chunk, the platform block inside it and sea lanterns on the four
     * inner corners. The palette comes from {@link BuiltInDimensions}.
     *
     * <p>Only the chunk object itself is touched - never {@code Level}. This method runs
     * while the chunk is being promoted to a full chunk, and any {@code Level#getBlockState}
     * / {@code Level#setBlock} from there asks {@code ServerChunkCache} for a chunk that is
     * still loading and parks the server thread (the client then hangs on "Saving world"
     * and nothing is ever written to disk). {@code LevelChunk} reads/writes stay inside the
     * chunk sections and only notify the light engine, which never loads chunks.
     */
    public static void decorateModularChunk(net.minecraft.world.level.chunk.LevelChunk chunk,
                                           BuiltInDimensions.Definition definition) {
        int baseX = chunk.getPos().getMinBlockX();
        int baseZ = chunk.getPos().getMinBlockZ();

        net.minecraft.world.level.block.Block body = definition.platform();
        net.minecraft.world.level.block.Block border = definition.border();

        // Worlds created before the platform was moved to PLATFORM_Y keep their own
        // generator (it is stored in level.dat), so only decorate when the expected
        // platform block is actually there - otherwise this would build floating rings.
        if (!chunk.getBlockState(new BlockPos(baseX, PLATFORM_Y, baseZ)).is(body)) {
            return;
        }

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                boolean corner = (dx == 1 || dx == 14) && (dz == 1 || dz == 14);
                boolean edge = dx == 0 || dx == 15 || dz == 0 || dz == 15;
                if (!corner && !edge) {
                    continue; // the flat layer already placed the body block
                }
                BlockPos pos = new BlockPos(baseX + dx, PLATFORM_Y, baseZ + dz);
                BlockState state = corner
                        ? definition.light().defaultBlockState()
                        : border.defaultBlockState();
                if (!chunk.getBlockState(pos).equals(state)) {
                    chunk.setBlockState(pos, state, false);
                }
            }
        }
        chunk.setUnsaved(true);
    }

    private static Holder<DimensionType> getOrCreateType(Registry<DimensionType> registry,
                                                         ResourceLocation id,
                                                         DimensionType type) {
        ResourceKey<DimensionType> key = ResourceKey.create(Registries.DIMENSION_TYPE, id);
        if (!registry.containsKey(id)) {
            Registry.register(registry, key, type);
        }
        return registry.getHolderOrThrow(key);
    }

    private static void unfreeze(Registry<?> registry) {
        if (registry instanceof MappedRegistry<?> mapped) {
            mapped.unfreeze();
        }
    }

    private static void freeze(Registry<?> registry) {
        if (registry instanceof MappedRegistry<?> mapped) {
            mapped.freeze();
        }
    }

    private static LevelStem makeLevelStem(Holder<DimensionType> dimType,
                                           Registry<Biome> biomeRegistry,
                                           List<FlatLayerInfo> layers,
                                           boolean generateStructures) {
        Holder<Biome> plainsHolder = biomeRegistry.getHolderOrThrow(
                ResourceKey.create(Registries.BIOME, new ResourceLocation("minecraft", "plains")));

        // 3-param constructor: structure overrides, biome, features list (empty for flat).
        // Optional.of(empty) = no structures at all; Optional.empty() = the biome's own structures.
        FlatLevelGeneratorSettings settings = new FlatLevelGeneratorSettings(
                generateStructures ? Optional.empty() : Optional.of(HolderSet.direct()),
                plainsHolder,
                new ArrayList<>());

        // Set layers via the public getter (returns mutable list)
        settings.getLayersInfo().clear();
        settings.getLayersInfo().addAll(layers);

        return new LevelStem(dimType, new FlatLevelSource(settings));
    }

    private static DimensionType createDimensionType(boolean doDaylightCycle, boolean doWeatherCycle,
                                                     boolean mobSpawnAllowed, boolean explosionBreakBlock,
                                                     int fixedBrightness) {
        OptionalLong fixedTime = doDaylightCycle ? OptionalLong.empty() : OptionalLong.of(6000L);
        float ambientLight = fixedBrightness >= 0 && fixedBrightness <= 15 ? fixedBrightness / 15.0F : 0.0F;

        return new DimensionType(
                fixedTime,
                true,    // hasSkyLight
                false,   // hasCeiling
                false,   // ultrawarm
                false,   // natural
                1.0D,    // coordinateScale
                false,   // bedWorks
                false,   // respawnAnchorWorks
                0,       // minY
                256,     // height
                256,     // logicalHeight
                net.minecraft.tags.BlockTags.INFINIBURN_OVERWORLD,
                net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD_EFFECTS,
                ambientLight,
                new DimensionType.MonsterSettings(
                        false,  // piglinSafe
                        false,  // hasRaids
                        net.minecraft.util.valueproviders.UniformInt.of(0, mobSpawnAllowed ? 7 : 0),
                        mobSpawnAllowed ? 15 : 0
                )
        );
    }
}