package io.odventure.extras.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Writes KubeJS-defined dimensions out as a data pack <b>inside the world</b>
 * ({@code <world>/datapacks/odventure_extras_dimensions/}).
 *
 * <p>Why this exists: a dimension that only exists because the mod injected it at runtime is
 * still recorded in the world's {@code level.dat}. The next time the world is opened, Minecraft
 * decodes {@code level.dat} <b>before</b> any server starts, so
 * {@code minecraft:dimension_type/<id>} cannot be resolved and the world refuses to load.
 *
 * <p>Why the world folder: an earlier build registered a synthetic pack through
 * {@code AddPackFindersEvent}. Mod-added packs enter the pack repository the client uses for
 * the "experimental features" check, which made the world-creation screen warn
 * ({@code selectWorld.warning.experimental.*}). A plain data pack inside the save has none of
 * that: it is exactly what a pack author would install by hand.
 */
public final class DimensionDatapackWriter {

    public static final String PACK_ID = "odventure_extras_dimensions";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final int PACK_FORMAT = 15;

    private DimensionDatapackWriter() {
    }

    /** {@code <world>/datapacks/odventure_extras_dimensions}, or {@code null} when unknown. */
    public static Path packRoot(MinecraftServer server) {
        Path worldDir = worldFolder(server);
        return worldDir == null ? null : worldDir.resolve("datapacks").resolve(PACK_ID);
    }

    /**
     * Resolves the save folder, accepting only a directory that really contains level.dat.
     * {@code getWorldPath} returns a meaningless path on integrated servers in some setups,
     * so the result is verified instead of trusted.
     */
    private static Path worldFolder(MinecraftServer server) {
        for (LevelResource resource : new LevelResource[]{LevelResource.LEVEL_DATA_FILE, LevelResource.ROOT}) {
            try {
                Path path = server.getWorldPath(resource);
                Path dir = resource == LevelResource.LEVEL_DATA_FILE
                        ? (path == null ? null : path.getParent())
                        : path;
                if (dir != null && Files.isRegularFile(dir.resolve("level.dat"))) {
                    return dir;
                }
            } catch (Exception ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    /** Rewrites the generated pack so it always matches the current script set. */
    public static void sync(MinecraftServer server, Collection<DimensionConfig> configs) {
        Path root = packRoot(server);
        if (root == null) {
            LOGGER.warn("[Odventure Extras] Script dimensions are only registered for this session - " +
                    "the world folder could not be resolved, so they cannot be written to disk.");
            return;
        }
        try {
            Files.createDirectories(root);
            writePackMeta(root);
            deleteRecursively(root.resolve("data"));
            int written = 0;
            for (DimensionConfig config : configs) {
                try {
                    if (writeDimension(root, config)) {
                        written++;
                    }
                } catch (Exception e) {
                    LOGGER.error("[Odventure Extras] Dimension '{}' could not be written to the world data pack: {}",
                            config.getId(), e.toString());
                }
            }
            LOGGER.info("[Odventure Extras] World data pack refreshed with {} script dimension(s) at {}",
                    written, root);
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] The script dimension data pack could not be written: {}", e.toString());
        }
    }

    private static void writePackMeta(Path root) throws Exception {
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", PACK_FORMAT);
        pack.addProperty("description", "Odventure Extras - dimensions defined by KubeJS scripts");
        JsonObject meta = new JsonObject();
        meta.add("pack", pack);
        Files.writeString(root.resolve("pack.mcmeta"), GSON.toJson(meta), StandardCharsets.UTF_8);
    }

    private static boolean writeDimension(Path root, DimensionConfig config) throws Exception {
        ResourceLocation id = config.getId();
        if (isBuiltInPreset(id)) {
            LOGGER.warn("[Odventure Extras] A script tried to define the built-in dimension '{}'; " +
                    "the built-in definition is kept.", id);
            return false;
        }

        Path typeFile = root.resolve("data").resolve(id.getNamespace())
                .resolve("dimension_type").resolve(id.getPath() + ".json");
        Path dimensionFile = root.resolve("data").resolve(id.getNamespace())
                .resolve("dimension").resolve(id.getPath() + ".json");

        Files.createDirectories(typeFile.getParent());
        Files.createDirectories(dimensionFile.getParent());

        Files.writeString(typeFile, GSON.toJson(dimensionTypeJson(config)), StandardCharsets.UTF_8);
        Files.writeString(dimensionFile, GSON.toJson(dimensionJson(config)), StandardCharsets.UTF_8);
        return true;
    }

    private static boolean isBuiltInPreset(ResourceLocation id) {
        return DimensionRegistry.isBuiltInDimension(id);
    }

    /** Mirrors {@code DimensionRegistry.createDimensionType} so runtime and data pack agree. */
    private static JsonObject dimensionTypeJson(DimensionConfig config) {
        JsonObject json = new JsonObject();
        if (!config.doDaylightCycle()) {
            json.addProperty("fixed_time", 6000L);
        }
        json.addProperty("has_skylight", true);
        json.addProperty("has_ceiling", false);
        json.addProperty("ultrawarm", false);
        json.addProperty("natural", false);
        json.addProperty("coordinate_scale", 1.0D);
        json.addProperty("bed_works", false);
        json.addProperty("respawn_anchor_works", false);
        // 1.20.1 keeps the monster settings flat on the dimension type itself.
        json.addProperty("piglin_safe", false);
        json.addProperty("has_raids", false);
        json.addProperty("min_y", 0);
        json.addProperty("height", 256);
        json.addProperty("logical_height", 256);
        json.addProperty("infiniburn", "#minecraft:infiniburn_overworld");
        json.addProperty("effects", "minecraft:overworld");

        int brightness = config.getFixedBrightness();
        float ambient = (brightness >= 0 && brightness <= 15) ? brightness / 15.0F : 0.0F;
        json.addProperty("ambient_light", ambient);

        if (config.isMobSpawnAllowed()) {
            JsonObject uniform = new JsonObject();
            uniform.addProperty("type", "minecraft:uniform");
            JsonObject value = new JsonObject();
            value.addProperty("min_inclusive", 0);
            value.addProperty("max_inclusive", 7);
            uniform.add("value", value);
            json.add("monster_spawn_light_level", uniform);
            json.addProperty("monster_spawn_block_light_limit", 15);
        } else {
            json.addProperty("monster_spawn_light_level", 0);
            json.addProperty("monster_spawn_block_light_limit", 0);
        }
        return json;
    }

    private static JsonObject dimensionJson(DimensionConfig config) {
        JsonObject settings = new JsonObject();
        settings.addProperty("biome", "minecraft:plains");
        settings.addProperty("lakes", false);
        settings.addProperty("features", false);
        if (!config.isGenerateStructures()) {
            // An empty structure override list means "no structures at all".
            settings.add("structure_overrides", new JsonArray());
        }

        JsonArray layers = new JsonArray();
        for (DimensionConfig.LayerConfig layer : config.getLayers()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("block", layer.getBlock().toString());
            entry.addProperty("height", layer.getHeight());
            layers.add(entry);
        }
        settings.add("layers", layers);

        JsonObject generator = new JsonObject();
        generator.addProperty("type", "minecraft:flat");
        generator.add("settings", settings);

        JsonObject json = new JsonObject();
        json.addProperty("type", config.getId().toString());
        json.add("generator", generator);
        return json;
    }

    private static void deleteRecursively(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(path)) {
            for (Path entry : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(entry);
            }
        }
    }
}
